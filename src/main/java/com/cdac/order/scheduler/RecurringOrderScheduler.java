package com.cdac.order.scheduler;

import com.cdac.order.service.RecurringOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Creates one normal Order for every due recurring plan.
 * Each plan runs in its own transaction, so one failing plan never blocks the others.
 */
@Component
public class RecurringOrderScheduler {

    private static final Logger log = LoggerFactory.getLogger(RecurringOrderScheduler.class);

    private final RecurringOrderService service;

    public RecurringOrderScheduler(RecurringOrderService service) {
        this.service = service;
    }

    // Default: every day at 02:00 (change with marketplace.recurring.cron)
    @Scheduled(cron = "${marketplace.recurring.cron:0 0 2 * * *}")
    public void processDueRecurringOrders() {

        List<Long> dueIds = service.findDuePlanIds();
        log.info("Recurring deliveries due: {}", dueIds.size());

        for (Long planId : dueIds) {
            try {
                service.generateDueOrder(planId);
                log.info("Processed recurring plan {}", planId);

            } catch (IllegalStateException | IllegalArgumentException e) {
                // Product inactive / out of stock: save the reason on the plan, do not pretend it worked
                log.warn("Recurring plan {} could not be delivered: {}", planId, e.getMessage());
                service.recordMissedDelivery(planId, e.getMessage());

            } catch (Exception e) {
                // Unexpected problem (e.g. database down): leave the plan untouched, it retries next run
                log.error("Recurring plan {} failed, will retry on next run", planId, e);
            }
        }
    }
}
