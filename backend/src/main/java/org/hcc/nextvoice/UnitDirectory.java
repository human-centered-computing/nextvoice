package org.hcc.nextvoice;

import tools.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.core.StreamReadConstraints;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import static org.hcc.nextvoice.DirectoryDiagnostics.Reason.*;

@Service
class UnitDirectory {
    @JsonIgnoreProperties(ignoreUnknown=true)
    record Unit(String id,String name,String parentId,boolean active,String category,String kind,boolean selectable) { }
    @JsonIgnoreProperties(ignoreUnknown=true)
    record Catalog(String institutionId,List<Unit> units) { }
    private final String base,institution,pool,localCredential;
    private final ObjectMapper json;
    private final OrgReaderToken reader;
    private final DirectoryDiagnostics diagnostics;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build();
    UnitDirectory(@Value("${nextvoice.nextorg.url}") String base,@Value("${nextvoice.nextorg.institution-id}") String institution,
                  @Value("${nextvoice.routing.default-pool}") String pool,
                  @Value("${NEXTVOICE_LOCAL_ORG_KEY:}") String localCredential,ObjectMapper json,OrgReaderToken reader,DirectoryDiagnostics diagnostics) {
        this.diagnostics=diagnostics;
        this.localCredential=localCredential;
        if(!localCredential.isBlank() && (!localCredential.matches("[A-Za-z0-9_-]{43}") || !base.equals("http://nextorg-routing:8101")))
            throw new IllegalArgumentException("Invalid local NextOrg routing configuration");
        this.reader=reader;this.base=base.replaceAll("/$","");this.institution=institution;this.pool=pool;
        this.json=tools.jackson.databind.json.JsonMapper.builder(tools.jackson.core.json.JsonFactory.builder()
            .streamReadConstraints(StreamReadConstraints.builder().maxStringLength(1000).maxNestingDepth(8).maxDocumentLength(1_048_576).build()).build()).configureForJackson2().build();
    }
    FeedbackApi.Destination destination(String id) {
        if(id==null)return new FeedbackApi.Destination("CENTRAL",pool,null,null,null);
        Catalog catalog=catalog();
        Unit selected=catalog.units().stream().filter(u -> u.active() && u.selectable() && Set.of("UNIT","PROGRAM").contains(u.kind()) && u.id().equals(id)).findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_unit"));
        return new FeedbackApi.Destination("UNIT",selected.id(),selected.id(),selected.name(),selected.kind());
    }
    Catalog catalog() {
        if (base.isBlank() || institution.isBlank()) throw unavailable(DIRECTORY_NOT_CONFIGURED);
        for (int attempt=0;attempt<2;attempt++) {
            String token;
            try { token=localCredential.isBlank() ? reader.token() : localCredential; }
            catch (HttpTimeoutException error) { throw unavailable(DIRECTORY_TIMEOUT); }
            catch (InterruptedException error) { Thread.currentThread().interrupt(); throw unavailable(DIRECTORY_UNAVAILABLE); }
            catch (Exception error) { throw unavailable(DIRECTORY_AUTH_FAILED); }

            HttpResponse<java.io.InputStream> response;
            try {
                var request=HttpRequest.newBuilder(URI.create(base+(localCredential.isBlank()?"/api/nextorg/routing-targets":"/internal/nextvoice/nextorg-routing-targets")+"?institutionId="+java.net.URLEncoder.encode(institution,java.nio.charset.StandardCharsets.UTF_8))).timeout(Duration.ofSeconds(3))
                    .header("Authorization","Bearer "+token).header("Accept","application/json").GET().build();
                response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
            } catch (HttpTimeoutException error) { throw unavailable(DIRECTORY_TIMEOUT); }
              catch (InterruptedException error) { Thread.currentThread().interrupt(); throw unavailable(DIRECTORY_UNAVAILABLE); }
              catch (Exception error) { throw unavailable(DIRECTORY_UNAVAILABLE); }

            try (var input=response.body()) {
                if (response.statusCode()==401 && attempt==0 && localCredential.isBlank()) { reader.invalidate(); continue; }
                if (response.statusCode()==401 || response.statusCode()==403) throw unavailable(DIRECTORY_AUTH_FAILED);
                if (response.statusCode()!=200) throw unavailable(DIRECTORY_UNAVAILABLE);
                var data=input.readNBytes(1_048_577);
                if (data.length>1_048_576) throw unavailable(DIRECTORY_INVALID_RESPONSE);
                Catalog catalog=json.readValue(data,Catalog.class);
                if (catalog==null||!institution.equals(catalog.institutionId())||catalog.units()==null||catalog.units().size()>10000)
                    throw unavailable(DIRECTORY_INVALID_RESPONSE);
                for (Unit unit:catalog.units()) if(unit==null||unit.id()==null||!unit.id().matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,99}")||unit.name()==null||unit.name().isBlank()||unit.name().length()>200||unit.kind()==null)
                    throw unavailable(DIRECTORY_INVALID_RESPONSE);
                return catalog;
            } catch (ResponseStatusException e) { throw e; }
              catch (Exception e) { throw unavailable(DIRECTORY_INVALID_RESPONSE); }
        }
        throw unavailable(DIRECTORY_AUTH_FAILED);
    }

    private ResponseStatusException unavailable(DirectoryDiagnostics.Reason reason) {
        diagnostics.report(reason);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"unit_directory_unavailable");
    }
}
