package com.example.webthoitrang.Service;

import com.example.webthoitrang.DTO.Request.RateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Service
public class GoshipService {

    @Value("${goship.api.base-url}")
    private String baseUrl;

    @Value("${goship.api.token}")
    private String token;

    @Autowired
    private RestTemplate restTemplate;

    
    public Object getRates(RateRequest request) {
        String url = baseUrl + "/rates";
        HttpEntity<RateRequest> entity = new HttpEntity<>(request, getHeaders());
        return restTemplate.postForObject(url, entity, Object.class);
    }

    
    public Object getTracking(String trackingNumber) {
        String url = baseUrl + "/trackings/" + trackingNumber;
        return fetchGet(url);
    }

    
    public Object getProvinces() {
        String url = baseUrl + "/cities";
        return fetchGet(url);
    }

    
    public Object getDistricts(String cityId) {
        String url = baseUrl + "/cities/" + cityId + "/districts";
        return fetchGet(url);
    }

    
    public Object getWards(String districtId) {
        String url = baseUrl + "/districts/" + districtId + "/wards";
        return fetchGet(url);
    }

    
    private Object fetchGet(String url) {
        HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
        try {
            return restTemplate.exchange(url, HttpMethod.GET, entity, Object.class).getBody();
        } catch (Exception e) {
            
            return null;
        }
    }

    
    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }
}