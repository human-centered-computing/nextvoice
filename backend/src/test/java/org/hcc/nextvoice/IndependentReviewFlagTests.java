package org.hcc.nextvoice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.*;

class IndependentReviewFlagTests {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withUserConfiguration(IndependentReviewApi.class)
        .withBean(IndependentReviews.class,
            () -> new IndependentReviews(JdbcClient.create(new DriverManagerDataSource("jdbc:h2:mem:review_flag_only")), new CenterAuthorization("synthetic.example")));

    @Test void leavesIndependentReviewRoutesUnregisteredUnlessExplicitlyEnabled() {
        runner.run(context -> assertFalse(context.containsBean("independentReviewApi")));
        runner.withPropertyValues("nextvoice.independent-review.enabled=false")
            .run(context -> assertFalse(context.containsBean("independentReviewApi")));
        runner.withPropertyValues("nextvoice.independent-review.enabled=true")
            .run(context -> assertNotNull(context.getBean(IndependentReviewApi.class)));
    }
}
