package com.nihongo.staff.service.monitor.vps;

import com.nihongo.staff.model.monitoring.MonitorEventRule.Severity;
import com.nihongo.staff.model.monitoring.MonitorVps;
import com.nihongo.staff.repository.MonitorEventStateRepository;
import com.nihongo.staff.repository.MonitorVpsRepository;
import com.nihongo.staff.service.monitor.collection.MetricCatalog;
import com.nihongo.staff.service.monitor.collection.NodeMetricSource;
import com.nihongo.staff.service.monitor.collection.PerfCollectionStore;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MonitorVpsListSeverityTest {
    @Test
    void listVpsReportsHighestOpenEventSeverityPerTarget() {
        var servers = mock(MonitorVpsRepository.class);
        var states = mock(MonitorEventStateRepository.class);
        var first = new MonitorVps();
        first.setVpsId(1L);
        first.setHostname("one");
        var second = new MonitorVps();
        second.setVpsId(2L);
        second.setHostname("two");
        when(servers.findAll(any(Sort.class))).thenReturn(List.of(first, second));
        when(states.findActiveSeverities()).thenReturn(List.of(
                new Object[]{1L, Severity.WARNING},
                new Object[]{1L, Severity.CRITICAL},
                new Object[]{1L, Severity.MINOR}));
        var service = new MonitorVpsService(servers, mock(NodeMetricSource.class), mock(MetricCatalog.class),
                mock(PerfCollectionStore.class), mock(PrometheusTargetService.class),
                mock(PlatformTransactionManager.class), states);

        var rows = service.listVps();

        assertEquals(Severity.CRITICAL, rows.get(0).getActiveSeverity());
        assertEquals(3, rows.get(0).getActiveEvents());
        assertNull(rows.get(1).getActiveSeverity());
        assertEquals(0, rows.get(1).getActiveEvents());
    }
}
