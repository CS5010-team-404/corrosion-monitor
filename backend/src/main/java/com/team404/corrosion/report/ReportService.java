package com.team404.corrosion.report;

import com.team404.corrosion.analytics.AnalyticsService;
import com.team404.corrosion.analytics.EquipmentRiskSummary;
import com.team404.corrosion.report.ReportSummary.EquipmentRisk;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR7: the summary behind the report page, the CSV and the PDF. */
@Service
public class ReportService {

    private final ReportRepository repository;
    private final AnalyticsService analytics;

    public ReportService(ReportRepository repository, AnalyticsService analytics) {
        this.repository = repository;
        this.analytics = analytics;
    }

    /** One read-only transaction, so the figures come from the same moment. */
    @Transactional(readOnly = true)
    public ReportSummary summary(ReportPeriod period) {
        return ReportCalculator.summarize(period, repository.alertsOpened(period), repository.escalations(period),
                repository.actionTypes(period), riskFigures(period.from(), period.to(), period.location()));
    }

    /**
     * Time in each risk level per equipment item, from analytics' stored assessments (location by name, null for all).
     * Items with no assessment in the period are left out; if none has one, the CSV and PDF say so.
     */
    List<EquipmentRisk> riskFigures(Instant from, Instant to, String location) {
        return analytics.riskSummary(from, to, location).stream().map(ReportService::toEquipmentRisk).toList();
    }

    static EquipmentRisk toEquipmentRisk(EquipmentRiskSummary s) {
        return new EquipmentRisk(s.equipmentId(), s.equipmentName(), s.locationName(), s.normalPct(), s.warningPct(),
                s.criticalPct());
    }
}
