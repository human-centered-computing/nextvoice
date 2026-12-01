package org.hcc.nextvoice;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
class OrgReaderToken extends ClientCredentialsToken {
    OrgReaderToken(@Value("${nextvoice.nextorg.token-url}") String url,@Value("${nextvoice.nextorg.client-id}") String client,@Value("${nextvoice.nextorg.client-secret}") String secret,ObjectMapper json){super(url,client,secret,json);}
}
