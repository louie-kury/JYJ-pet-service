package com.louiekury.pet.global.config;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.cloud.netflix.eureka.EurekaInstanceConfigBean;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EurekaInstanceSettingsTest {
    @Test
    void defaultsToServiceHostname() throws Exception {
        assertThat(hostName(Map.of())).isEqualTo("pet-service");
    }

    @Test
    void canPreferHostname() throws Exception {
        assertThat(hostName(Map.of("EUREKA_PREFER_IP_ADDRESS", "false"))).isEqualTo("pet-service");
    }

    @Test
    void prefersStandardFlagAndRegisteredHostname() throws Exception {
        assertThat(hostName(Map.of("EUREKA_INSTANCE_PREFER_IP_ADDRESS", "false",
            "EUREKA_PREFER_IP_ADDRESS", "true", "EUREKA_INSTANCE_HOSTNAME", "pet-service")))
            .isEqualTo("pet-service");
    }

    @Test
    void missingIpKeepsDetectedAddress() throws Exception {
        assertThat(hostName(Map.of("EUREKA_PREFER_IP_ADDRESS", "true"))).isEqualTo("192.0.2.10");
    }

    @Test
    void explicitIpOverridesDetectedAddress() throws Exception {
        assertThat(hostName(Map.of("EUREKA_PREFER_IP_ADDRESS", "true",
            "EUREKA_INSTANCE_IP_ADDRESS", "192.0.2.20"))).isEqualTo("192.0.2.20");
    }

    private String hostName(Map<String, Object> variables) throws Exception {
        var environment = new StandardEnvironment();
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource("testEnv", variables));
        for (var source : new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yaml"))) {
            environment.getPropertySources().addLast(source);
        }
        var host = new InetUtils.HostInfo();
        host.setHostname("detected-host");
        host.setIpAddress("192.0.2.10");
        var inetUtils = mock(InetUtils.class);
        when(inetUtils.findFirstNonLoopbackHostInfo()).thenReturn(host);
        var instance = new EurekaInstanceConfigBean(inetUtils);
        Binder.get(environment).bind("eureka.instance", Bindable.ofInstance(instance));
        return instance.getHostName(false);
    }
}
