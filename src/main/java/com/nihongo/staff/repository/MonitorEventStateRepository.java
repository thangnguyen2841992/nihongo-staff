package com.nihongo.staff.repository;

import com.nihongo.staff.model.monitoring.MonitorEventState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MonitorEventStateRepository extends JpaRepository<MonitorEventState, Long> {
    List<MonitorEventState> findByRuleIdIn(List<Long> ids);
    void deleteByRuleId(Long id);

    /** Mỗi dòng: [vpsId (Long), severity (MonitorEventRule.Severity)] của các event đang mở thuộc rule còn bật. */
    @Query("select r.vpsId, r.severity from MonitorEventState s join MonitorEventRule r on r.ruleId = s.ruleId"
            + " where s.active = true and r.enabled = true")
    List<Object[]> findActiveSeverities();
}
