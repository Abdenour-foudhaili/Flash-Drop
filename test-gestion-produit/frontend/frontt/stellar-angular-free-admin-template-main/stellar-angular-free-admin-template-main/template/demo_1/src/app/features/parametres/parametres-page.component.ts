import { Component } from '@angular/core';

@Component({
  selector: 'app-parametres-page',
  templateUrl: './parametres-page.component.html',
  styleUrls: ['./parametres-page.component.scss'],
})
export class ParametresPageComponent {
  gatewayUrl = 'https://api.flashdrop.local';
  keycloakRealm = 'flashdrop';
  defaultCurrency = 'EUR';
  lowStockDefault = 20;
  notifyOnPaymentFailure = true;

  onPrimaryAction(): void {
    /* TODO: persistance configuration (API / fichier env) */
  }
}
