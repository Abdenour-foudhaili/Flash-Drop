export interface DashboardKpi {
  id: string;
  label: string;
  value: string | number;
  hint: string;
  iconClass: string;
  tone: 'primary' | 'success' | 'warning' | 'danger' | 'info';
}

export interface ActivityItem {
  id: string;
  title: string;
  detail: string;
  at: string;
  tone: 'primary' | 'success' | 'warning' | 'danger' | 'info';
}
