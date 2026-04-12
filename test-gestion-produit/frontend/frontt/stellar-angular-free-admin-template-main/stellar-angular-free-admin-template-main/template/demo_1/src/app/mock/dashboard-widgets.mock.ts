import { ActivityItem, DashboardKpi } from '../core/models/dashboard.model';

export const MOCK_DASHBOARD_KPIS: DashboardKpi[] = [
  {
    id: 'active-products',
    label: 'Produits actifs',
    value: 184,
    hint: '+12 cette semaine',
    iconClass: 'icon-grid',
    tone: 'primary',
  },
  {
    id: 'live-flash',
    label: 'Ventes flash en cours',
    value: 5,
    hint: "2 se terminent dans moins d'1 h",
    iconClass: 'icon-energy',
    tone: 'warning',
  },
  {
    id: 'orders-today',
    label: "Commandes aujourd'hui",
    value: 237,
    hint: 'Panier moy. 86 €',
    iconClass: 'icon-basket-loaded',
    tone: 'info',
  },
  {
    id: 'payments-ok',
    label: 'Paiements validés',
    value: 412,
    hint: '24 h glissantes',
    iconClass: 'icon-wallet',
    tone: 'success',
  },
  {
    id: 'critical-stock',
    label: 'Stock critique',
    value: 9,
    hint: 'SKU sous seuil sécurité',
    iconClass: 'icon-layers',
    tone: 'danger',
  },
  {
    id: 'notifications-sent',
    label: 'Notifications envoyées',
    value: 1580,
    hint: 'Emails + SMS + push',
    iconClass: 'icon-speech',
    tone: 'primary',
  },
];

export const MOCK_ACTIVITY_FEED: ActivityItem[] = [
  {
    id: 'act-1',
    title: 'Paiement capturé',
    detail: 'Commande FD-2026-04281 — Carte 3-D Secure OK',
    at: 'il y a 2 min',
    tone: 'success',
  },
  {
    id: 'act-2',
    title: 'Stock critique',
    detail: 'Enceinte portable FD-SP-44 — entrepôt Lille (3 dispo)',
    at: 'il y a 14 min',
    tone: 'danger',
  },
  {
    id: 'act-3',
    title: 'Vente flash',
    detail: 'Midnight Drop Audio — 92 % des unités vendues',
    at: 'il y a 32 min',
    tone: 'warning',
  },
  {
    id: 'act-4',
    title: 'Notification',
    detail: 'Campagne FLASH_REMINDER — 1 240 destinataires en file',
    at: 'il y a 1 h',
    tone: 'info',
  },
];

export const MOCK_ORDER_VOLUME_WEEK = {
  labels: ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'],
  data: [120, 190, 155, 210, 268, 310, 237],
} as const;
