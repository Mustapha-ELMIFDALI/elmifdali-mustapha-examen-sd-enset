import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bg-primary mb-4">
      <div class="container">
        <span class="navbar-brand"><i class="bi bi-bank"></i> E-Bank</span>
        <ul class="navbar-nav">
          <li class="nav-item"><a class="nav-link" routerLink="/beneficiaires" routerLinkActive="active">Beneficiaires</a></li>
          <li class="nav-item"><a class="nav-link" routerLink="/virements" routerLinkActive="active">Virements</a></li>
          <li class="nav-item"><a class="nav-link" routerLink="/assistant" routerLinkActive="active">Assistant</a></li>
        </ul>
      </div>
    </nav>
    <main class="container pb-4">
      <router-outlet />
    </main>
  `
})
export class App {}
