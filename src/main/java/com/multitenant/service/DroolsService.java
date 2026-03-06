package com.multitenant.service;

import com.multitenant.dto.OrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DroolsService {
    
    private final KieContainer kieContainer;
    
    public OrderRequest applyRules(OrderRequest order) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(order);
            int rulesFired = kieSession.fireAllRules();
            log.info("Rules fired: {} for order: {}", rulesFired, order.getOrderId());
            return order;
        } finally {
            kieSession.dispose();
        }
    }
}
