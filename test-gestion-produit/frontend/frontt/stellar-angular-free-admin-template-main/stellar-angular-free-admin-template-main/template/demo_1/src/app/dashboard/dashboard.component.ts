import { Component, OnInit } from '@angular/core';
import { ChartDataSets, ChartOptions } from 'chart.js';
import { Color, Label } from 'ng2-charts';
import { ActivityItem, DashboardKpi } from '../core/models/dashboard.model';
import { FlashSale } from '../core/models/flash-sale.model';
import { FlashdropMockService } from '../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
})
export class DashboardComponent implements OnInit {
  kpis: DashboardKpi[] = [];
  activity: ActivityItem[] = [];
  flashSales: FlashSale[] = [];

  lineChartData: ChartDataSets[] = [{ data: [], label: 'Commandes (7 jours)' }];
  lineChartLabels: Label[] = [];
  lineChartOptions: ChartOptions & { legend?: any } = {
    responsive: true,
    maintainAspectRatio: false,
    legend: { display: true, position: 'top' as 'top' },
    scales: {
      xAxes: [{ gridLines: { display: false } }],
      yAxes: [
        {
          ticks: { beginAtZero: true },
          gridLines: { color: 'rgba(0,0,0,0.06)' },
        },
      ],
    },
  };
  lineChartColors: Color[] = [
    {
      borderColor: '#6469df',
      backgroundColor: 'rgba(100, 105, 223, 0.08)',
      pointBackgroundColor: '#6469df',
      pointBorderColor: '#fff',
      pointHoverBackgroundColor: '#fff',
      pointHoverBorderColor: '#6469df',
    },
  ];
  lineChartLegend = true;
  lineChartType = 'line' as const;

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getDashboardKpis().subscribe((k) => (this.kpis = k));
    this.mock.getRecentActivity().subscribe((a) => (this.activity = a));
    this.mock.getFlashSalesPreview().subscribe((f) => (this.flashSales = f));
    this.mock.getOrderVolumeChart().subscribe((c) => {
      this.lineChartLabels = c.labels;
      this.lineChartData = [{ data: c.data, label: 'Commandes (7 jours)' }];
    });
  }

  toneClass(tone: DashboardKpi['tone']): string {
    return `tone-${tone}`;
  }

  flashUnitsRemaining(s: FlashSale): number {
    return Math.max(0, s.maxUnits - s.unitsSold);
  }

  flashStatusClass(st: FlashSale['status']): string {
    switch (st) {
      case 'live':
        return 'badge-success';
      case 'scheduled':
        return 'badge-info';
      case 'paused':
        return 'badge-warning';
      case 'ended':
        return 'badge-secondary';
      default:
        return 'badge-light';
    }
  }

  flashStatusLabel(st: FlashSale['status']): string {
    const map: Record<FlashSale['status'], string> = {
      scheduled: 'Planifiée',
      live: 'En cours',
      paused: 'Pause',
      ended: 'Terminée',
    };
    return map[st];
  }

}
