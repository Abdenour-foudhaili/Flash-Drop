import { Component, OnInit } from '@angular/core';
import { User, UserRealService } from '../../core/services/user-real.service';

@Component({
  selector: 'app-utilisateurs-page',
  templateUrl: './utilisateurs-page.component.html',
  styleUrls: ['./utilisateurs-page.component.scss'],
})
export class UtilisateursPageComponent implements OnInit {
  users: User[] = [];
  selectedUser: Partial<User> | null = null;

  constructor(private userService: UserRealService) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.userService.getAllUsers().subscribe(
      (u) => (this.users = u),
      (err) => console.error('Erreur chargement utilisateurs', err)
    );
  }

  onToggleStatus(user: User): void {
    this.userService.toggleStatus(user.id).subscribe(() => this.loadUsers());
  }

  onEdit(user: User): void {
    this.selectedUser = { ...user };
  }

  onSave(): void {
    if (this.selectedUser && this.selectedUser.id) {
      this.userService.updateUser(this.selectedUser.id, this.selectedUser).subscribe(() => {
        this.selectedUser = null;
        this.loadUsers();
      });
    }
  }

  onDelete(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer cet utilisateur ?')) {
      this.userService.deleteUser(id).subscribe(() => this.loadUsers());
    }
  }
}
