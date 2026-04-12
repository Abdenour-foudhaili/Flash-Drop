import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { StocksPageComponent } from './stocks/stocks-page.component';
import { CommandesPageComponent } from './commandes/commandes-page.component';
import { PaiementsPageComponent } from './paiements/paiements-page.component';
import { NotificationsPageComponent } from './notifications/notifications-page.component';
import { UtilisateursPageComponent } from './utilisateurs/utilisateurs-page.component';
import { VentesFlashPageComponent } from './ventes-flash/ventes-flash-page.component';
import { ParametresPageComponent } from './parametres/parametres-page.component';

const FEATURE_PAGES = [
  StocksPageComponent,
  CommandesPageComponent,
  PaiementsPageComponent,
  NotificationsPageComponent,
  UtilisateursPageComponent,
  VentesFlashPageComponent,
  ParametresPageComponent,
];

@NgModule({
  declarations: [...FEATURE_PAGES],
  imports: [CommonModule, FormsModule],
})
export class FeaturesModule {}
