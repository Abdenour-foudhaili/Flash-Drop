import { Component, OnInit } from '@angular/core';
import {
  NotificationChannel,
  NotificationDeliveryStatus,
  NotificationRecord,
} from '../../mock/notifications.mock';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-notifications-page',
  templateUrl: './notifications-page.component.html',
  styleUrls: ['./notifications-page.component.scss'],
})
export class NotificationsPageComponent implements OnInit {
  notifications: NotificationRecord[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getNotifications().subscribe((n) => (this.notifications = n));
  }

  onPrimaryAction(): void {
    /* TODO: composer campagne / test d’envoi */
  }

  channelLabel(c: NotificationChannel): string {
    const map: Record<NotificationChannel, string> = {
      email: 'Email',
      sms: 'SMS',
      push: 'Push',
    };
    return map[c];
  }

  statusLabel(s: NotificationDeliveryStatus): string {
    const map: Record<NotificationDeliveryStatus, string> = {
      sent: 'Envoyé',
      queued: 'En file',
      failed: 'Échec',
    };
    return map[s];
  }

  statusClass(s: NotificationDeliveryStatus): string {
    switch (s) {
      case 'sent':
        return 'badge-success';
      case 'queued':
        return 'badge-warning';
      case 'failed':
        return 'badge-danger';
      default:
        return 'badge-light';
    }
  }
}
