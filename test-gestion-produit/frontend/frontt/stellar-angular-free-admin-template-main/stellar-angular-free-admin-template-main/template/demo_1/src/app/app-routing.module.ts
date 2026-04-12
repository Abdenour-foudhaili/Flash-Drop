import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { StocksPageComponent } from './features/stocks/stocks-page.component';
import { CommandesPageComponent } from './features/commandes/commandes-page.component';
import { PaiementsPageComponent } from './features/paiements/paiements-page.component';
import { NotificationsPageComponent } from './features/notifications/notifications-page.component';
import { UtilisateursPageComponent } from './features/utilisateurs/utilisateurs-page.component';
import { VentesFlashPageComponent } from './features/ventes-flash/ventes-flash-page.component';
import { ParametresPageComponent } from './features/parametres/parametres-page.component';

const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', loadChildren: () => import('./dashboard/dashboard.module').then((m) => m.DashboardModule) },
  { path: 'produits', loadChildren: () => import('./features/produits/produits.module').then((m) => m.ProduitsModule) },
  { path: 'stocks', component: StocksPageComponent },
  { path: 'commandes', component: CommandesPageComponent },
  { path: 'paiements', component: PaiementsPageComponent },
  { path: 'notifications', component: NotificationsPageComponent },
  { path: 'utilisateurs', component: UtilisateursPageComponent },
  { path: 'ventes-flash', component: VentesFlashPageComponent },
  { path: 'parametres', component: ParametresPageComponent },
  { path: 'user-pages', loadChildren: () => import('./user-pages/user-pages.module').then((m) => m.UserPagesModule) },
  { path: 'error-pages', loadChildren: () => import('./error-pages/error-pages.module').then((m) => m.ErrorPagesModule) },
  { path: '**', redirectTo: '/dashboard' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
