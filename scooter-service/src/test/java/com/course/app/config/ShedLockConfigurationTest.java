package com.course.app.config;

import com.course.app.scheduler.FleetHealthCheckScheduler;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ShedLockConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @Test
    void configuresJdbcLockProviderAndLocksScheduledFleetCheck() throws Exception {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(LockProvider.class);
            assertThat(context.getBean(LockProvider.class))
                    .isInstanceOf(net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider.class);
        });

        var method = FleetHealthCheckScheduler.class.getMethod("scheduledFleetHealthCheck");
        assertThat(method.getAnnotation(Scheduled.class)).isNotNull();
        assertThat(method.getAnnotation(SchedulerLock.class).name()).isEqualTo("fleetHealthCheckLock");
        assertThat(method.getAnnotation(SchedulerLock.class).lockAtLeastFor()).isEqualTo("PT10S");
        assertThat(method.getAnnotation(SchedulerLock.class).lockAtMostFor()).isEqualTo("PT2M");
    }

    @Configuration(proxyBeanMethods = false)
    @Import(ShedLockConfiguration.class)
    static class TestConfiguration {

        @Bean
        JdbcTemplate jdbcTemplate() {
            return new JdbcTemplate(mock(DataSource.class));
        }
    }
}
