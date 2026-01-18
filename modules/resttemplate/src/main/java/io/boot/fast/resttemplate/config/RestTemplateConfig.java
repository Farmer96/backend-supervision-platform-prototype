package io.boot.fast.resttemplate.config;

import io.boot.fast.resttemplate.RestRequest;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * @author qq on 2021/11/16
 */
@Configuration
public class RestTemplateConfig {

    private static final Logger log = LoggerFactory.getLogger(RestTemplateConfig.class);

    @Bean
    @ConditionalOnMissingBean(RestTemplate.class)
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().set(1, new StringHttpMessageConverter(StandardCharsets.UTF_8));
        ClientHttpRequestFactory requestFactory = restTemplate.getRequestFactory();
        //配置简单的默认，如果需要可以自行扩展其他的请求配置，比如说基于httpClient
        if (requestFactory instanceof SimpleClientHttpRequestFactory) {
            SimpleClientHttpRequestFactory simpleClientHttpRequestFactory = (SimpleClientHttpRequestFactory) requestFactory;
            //连接超时
            simpleClientHttpRequestFactory.setConnectTimeout(10000);
            //数据读取超时时间
            simpleClientHttpRequestFactory.setReadTimeout(10000);
        }
        //自定义错误处理
        restTemplate.setErrorHandler(new RestRequest.RestErrorHandler());
        return restTemplate;
    }

    /**
     * 绕过SSL验证
     */
    public static HttpComponentsClientHttpRequestFactory generateHttpRequestFactory()
            throws NoSuchAlgorithmException, KeyManagementException, KeyStoreException {
        TrustStrategy acceptingTrustStrategy = (x509Certificates, authType) -> true;
        SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy).build();
        SSLConnectionSocketFactory connectionSocketFactory = new SSLConnectionSocketFactory(sslContext,
                new NoopHostnameVerifier());

        HttpClientBuilder httpClientBuilder = HttpClients.custom();
        httpClientBuilder.setSSLSocketFactory(connectionSocketFactory);
        CloseableHttpClient httpClient = httpClientBuilder.build();
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        // 连接不够用的等待时间
        factory.setConnectionRequestTimeout(10000);
        // 连接超时
        factory.setConnectTimeout(10000);
        // 数据读取超时时间
        factory.setReadTimeout(10000);
        factory.setHttpClient(httpClient);
        return factory;
    }

    public static class NoSslRestTemplate {
        private static RestTemplate restTemplate = null;

        public static RestTemplate getRestTemplate() {
            if (restTemplate == null) {
                log.info("构造绕过SSL的restTemplate");
                try {
                    restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
                } catch (NoSuchAlgorithmException | KeyStoreException | KeyManagementException e) {
                    log.error("构造no ssl restTemplate异常", e);
                }
            }
            return restTemplate;
        }
    }
}
