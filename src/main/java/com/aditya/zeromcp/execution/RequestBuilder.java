package com.aditya.zeromcp.execution;

import com.aditya.zeromcp.auth.Authenticator;
import com.aditya.zeromcp.config.Auth;
import com.aditya.zeromcp.openapi.ApiOperation;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class RequestBuilder {

    HttpRequest build(String baseUrl, Auth auth, ApiOperation operation, Map<String, Object> arguments) {
        if(baseUrl.endsWith("/")){
            baseUrl = baseUrl.substring(0,baseUrl.length()-1);
        }
        String path = operation.path();

        List<String> queryParamList = new ArrayList<>();
        HttpRequest.Builder builder = HttpRequest.newBuilder().GET().timeout(Duration.ofSeconds(10));

        for(ApiOperation.Parameter param : operation.parameters()){
            Object argVal = arguments.get(param.name());
            if(argVal == null){
                if(param.required()) {
                    throw new IllegalArgumentException("Missing required argument: " + param.name());
                }else{
                    continue;
                }
            }
            if(param.in().equals(ApiOperation.Parameter.Location.PATH)){
                String val = argVal.toString();
                if(val.isEmpty() || val.equals(".") || val.equals("..")){
                    throw new IllegalArgumentException("Invalid value for path parameter: " + param.name());
                }
                String encoded = URLEncoder.encode(val,StandardCharsets.UTF_8);
                encoded = encoded.replaceAll("\\+","%20");
                path = path.replace("{" + param.name() + "}", encoded);
            }else if(param.in().equals(ApiOperation.Parameter.Location.QUERY)){
                List<?> pairs = argVal instanceof List<?> list? list : List.of(argVal.toString());
                for(Object item : pairs){
                    String pair = URLEncoder.encode(param.name(),StandardCharsets.UTF_8) + "=" + URLEncoder.encode(item.toString(),StandardCharsets.UTF_8);
                    queryParamList.add(pair);
                }
            }else if(param.in().equals(ApiOperation.Parameter.Location.HEADER)){
                builder.header(param.name(), argVal.toString());
            }
        }

        String queryParams = !queryParamList.isEmpty() ? "?" + String.join("&",queryParamList) : "";

        URI uri = URI.create(baseUrl + path + queryParams);

        builder.uri(uri);
        Authenticator.from(auth).apply(builder);

        return builder.build();
    }
}
