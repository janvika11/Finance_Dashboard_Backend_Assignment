package com.finance.dashboard.service;

import com.finance.dashboard.dto.DashboardSummaryResponse;

/**
 * Service interface for dashboard summary operations.
 * Provides aggregated financial data for the dashboard.
 */
public interface DashboardService {

    /**
     * Returns complete dashboard summary for logged in user.
     * Includes totals, category breakdown and recent transactions.
     * @param userEmail email of logged in user
     * @return DashboardSummaryResponse with all summary data
     */
    DashboardSummaryResponse getDashboardSummary(String userEmail);
}