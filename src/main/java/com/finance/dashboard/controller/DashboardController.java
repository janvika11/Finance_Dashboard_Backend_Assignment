package com.finance.dashboard.controller;

import com.finance.dashboard.dto.DashboardSummaryResponse;
import com.finance.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for dashboard summary endpoints.
 * Returns aggregated financial data for the dashboard.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Returns complete dashboard summary for logged in user.
     * Includes total income, expenses, net balance,
     * category breakdown and recent transactions.
     * @param userDetails logged in user details
     * @return DashboardSummaryResponse with all summary data
     */
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                dashboardService.getDashboardSummary(
                        userDetails.getUsername()));
    }
}
