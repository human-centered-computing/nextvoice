package org.hcc.nextvoice;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
class IdentityReaderToken extends ClientCredentialsToken {
    IdentityReaderToken(@Value("${nextvoice.identity.token-url}") String url,@Value("${nextvoice.identity.client-id}") String client,@Value("${nextvoice.identity.client-secret}") String secret,ObjectMapper json){super(url,client,secret,json);}
}
