import { Component, OnInit } from '@angular/core';
import { BackOfficeRole, BackOfficeUser } from '../../mock/users.mock';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-utilisateurs-page',
  templateUrl: './utilisateurs-page.component.html',
  styleUrls: ['./utilisateurs-page.component.scss'],
})
export class UtilisateursPageComponent implements OnInit {
  users: BackOfficeUser[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getUsers().subscribe((u) => (this.users = u));
  }

  onPrimaryAction(): void {
    /* TODO: invitation utilisateur Keycloak */
  }

  roleLabel(r: BackOfficeRole): string {
    const map: Record<BackOfficeRole, string> = {
      admin: 'Administrateur',
      ops: 'Opérations',
      support: 'Support',
      finance: 'Finance',
    };
    return map[r];
  }
}
