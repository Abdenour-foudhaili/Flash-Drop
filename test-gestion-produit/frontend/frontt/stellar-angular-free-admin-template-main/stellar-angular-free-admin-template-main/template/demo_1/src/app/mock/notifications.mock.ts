export type NotificationChannel = 'email' | 'sms' | 'push';

export type NotificationDeliveryStatus = 'sent' | 'queued' | 'failed';

export interface NotificationRecord {
  id: string;
  channel: NotificationChannel;
  subject: string;
  recipient: string;
  sentAt: string;
  status: NotificationDeliveryStatus;
  templateCode: string;
}

export const MOCK_NOTIFICATIONS: NotificationRecord[] = [
  {
    id: 'ntf-1001',
    channel: 'email',
    subject: 'Votre commande FlashDrop est confirmée',
    recipient: 'c.martin@mail.test',
    sentAt: '2026-04-03T09:14:00Z',
    status: 'sent',
    templateCode: 'ORDER_CONFIRMED',
  },
  {
    id: 'ntf-1002',
    channel: 'sms',
    subject: 'Code OTP connexion',
    recipient: '+33 6 ** ** 12 34',
    sentAt: '2026-04-03T09:02:00Z',
    status: 'sent',
    templateCode: 'OTP_LOGIN',
  },
  {
    id: 'ntf-1003',
    channel: 'push',
    subject: 'Une vente flash démarre dans 15 min',
    recipient: 'app:user:8821',
    sentAt: '2026-04-03T08:45:00Z',
    status: 'queued',
    templateCode: 'FLASH_REMINDER',
  },
  {
    id: 'ntf-1004',
    channel: 'email',
    subject: 'Réapprovisionnement : SSD NVMe 2 To',
    recipient: 'ops@flashdrop.io',
    sentAt: '2026-04-03T06:00:00Z',
    status: 'sent',
    templateCode: 'STOCK_ALERT_INTERNAL',
  },
  {
    id: 'ntf-1005',
    channel: 'email',
    subject: 'Votre paiement n’a pas pu être traité',
    recipient: 'l.petit@mail.test',
    sentAt: '2026-04-03T08:12:00Z',
    status: 'failed',
    templateCode: 'PAYMENT_FAILED',
  },
];
