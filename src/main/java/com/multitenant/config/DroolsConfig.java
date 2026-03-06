package com.multitenant.config;

import lombok.extern.slf4j.Slf4j;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.KieModule;
import org.kie.api.builder.Message;
import org.kie.api.runtime.KieContainer;
import org.kie.internal.io.ResourceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

@Slf4j
@Configuration
public class DroolsConfig {
    
    private static final String RULES_PATH = "rules/";
    
    @Bean
    public KieContainer kieContainer() {
        KieServices kieServices = KieServices.Factory.get();
        KieFileSystem kieFileSystem = kieServices.newKieFileSystem();
        
        try {
            // Load all .drl files from rules directory
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath*:" + RULES_PATH + "*.drl");
            
            if (resources.length == 0) {
                log.warn("No rule files found in classpath:{}", RULES_PATH);
            }
            
            for (Resource resource : resources) {
                log.info("Loading rule file: {}", resource.getFilename());
                kieFileSystem.write(ResourceFactory.newClassPathResource(
                    RULES_PATH + resource.getFilename()));
            }
            
            KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem);
            kieBuilder.buildAll();
            
            if (kieBuilder.getResults().hasMessages(Message.Level.ERROR)) {
                log.error("Errors building Drools rules:");
                kieBuilder.getResults().getMessages(Message.Level.ERROR)
                    .forEach(msg -> log.error(msg.toString()));
                throw new RuntimeException("Error building Drools rules");
            }
            
            KieModule kieModule = kieBuilder.getKieModule();
            KieContainer kieContainer = kieServices.newKieContainer(kieModule.getReleaseId());
            
            log.info("Drools KieContainer initialized successfully");
            return kieContainer;
            
        } catch (Exception e) {
            log.error("Failed to initialize Drools KieContainer", e);
            throw new RuntimeException("Failed to initialize Drools", e);
        }
    }
}
