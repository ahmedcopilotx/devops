import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, Observable } from 'rxjs';
import { ApiService, Entreprise, Equipe, Projet, ProjetDetaille } from './api.service';

type Section = 'entreprises' | 'equipes' | 'projets' | 'details';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly api = inject(ApiService);

  activeSection: Section = 'entreprises';
  entreprises: Entreprise[] = [];
  equipes: Equipe[] = [];
  projets: Projet[] = [];
  details: ProjetDetaille[] = [];
  loading = true;
  saving = false;
  errorMessage = '';
  successMessage = '';
  editing: { section: Section; id: number } | null = null;

  entrepriseForm = { nom: '', adresse: '' };
  equipeForm = { nom: '', specialite: '', entrepriseId: null as number | null };
  projetForm = { sujet: '' };
  detailForm = { description: '', technologie: '', coutProvisoire: null as number | null, dateDebut: '' };

  ngOnInit(): void {
    this.refreshAll();
  }

  get pageTitle(): string {
    const titles: Record<Section, string> = {
      entreprises: 'Companies',
      equipes: 'Teams',
      projets: 'Projects',
      details: 'Project details',
    };
    return titles[this.activeSection];
  }

  get activeCount(): number {
    const counts: Record<Section, number> = {
      entreprises: this.entreprises.length,
      equipes: this.equipes.length,
      projets: this.projets.length,
      details: this.details.length,
    };
    return counts[this.activeSection];
  }

  selectSection(section: Section): void {
    this.activeSection = section;
    this.cancelEdit();
    this.errorMessage = '';
    this.successMessage = '';
  }

  refreshAll(): void {
    this.loading = true;
    this.errorMessage = '';
    forkJoin({
      entreprises: this.api.getEntreprises(),
      equipes: this.api.getEquipes(),
      projets: this.api.getProjets(),
      details: this.api.getDetails(),
    }).subscribe({
      next: (data) => {
        this.entreprises = data.entreprises;
        this.equipes = data.equipes;
        this.projets = data.projets;
        this.details = data.details;
        this.loading = false;
      },
      error: (error: HttpErrorResponse) => {
        this.loading = false;
        this.showError('Loading records', error);
      },
    });
  }

  saveEntreprise(): void {
    const payload = { ...this.entrepriseForm };
    const request = this.editing?.section === 'entreprises'
      ? this.api.updateEntreprise({ id: this.editing.id, ...payload })
      : this.api.addEntreprise(payload);
    this.mutate(request, 'Company saved.', () => {
      this.entrepriseForm = { nom: '', adresse: '' };
      this.editing = null;
    });
  }

  editEntreprise(item: Entreprise): void {
    this.editing = { section: 'entreprises', id: item.id };
    this.entrepriseForm = { nom: item.nom, adresse: item.adresse };
  }

  saveEquipe(): void {
    const entreprise = this.entreprises.find((item) => item.id === this.equipeForm.entrepriseId) ?? null;
    const payload = {
      nom: this.equipeForm.nom,
      specialite: this.equipeForm.specialite,
      entreprise,
    };
    const request = this.editing?.section === 'equipes'
      ? this.api.updateEquipe({ id: this.editing.id, ...payload })
      : this.api.addEquipe(payload);
    this.mutate(request, 'Team saved.', () => {
      this.equipeForm = { nom: '', specialite: '', entrepriseId: null };
      this.editing = null;
    });
  }

  editEquipe(item: Equipe): void {
    this.editing = { section: 'equipes', id: item.id };
    this.equipeForm = {
      nom: item.nom,
      specialite: item.specialite,
      entrepriseId: item.entreprise?.id ?? null,
    };
  }

  saveProjet(): void {
    const payload = { ...this.projetForm };
    const request = this.editing?.section === 'projets'
      ? this.api.updateProjet({ id: this.editing.id, ...payload })
      : this.api.addProjet(payload);
    this.mutate(request, 'Project saved.', () => {
      this.projetForm = { sujet: '' };
      this.editing = null;
    });
  }

  editProjet(item: Projet): void {
    this.editing = { section: 'projets', id: item.id };
    this.projetForm = { sujet: item.sujet };
  }

  saveDetail(): void {
    const payload = { ...this.detailForm, dateDebut: this.detailForm.dateDebut || null };
    const request = this.editing?.section === 'details'
      ? this.api.updateDetail({ id: this.editing.id, ...payload })
      : this.api.addDetail(payload);
    this.mutate(request, 'Project detail saved.', () => {
      this.detailForm = { description: '', technologie: '', coutProvisoire: null, dateDebut: '' };
      this.editing = null;
    });
  }

  editDetail(item: ProjetDetaille): void {
    this.editing = { section: 'details', id: item.id };
    this.detailForm = {
      description: item.description,
      technologie: item.technologie,
      coutProvisoire: item.coutProvisoire,
      dateDebut: item.dateDebut ?? '',
    };
  }

  deleteRecord(section: Section, id: number): void {
    if (!window.confirm('Delete this record?')) {
      return;
    }

    const requests: Record<Section, Observable<void>> = {
      entreprises: this.api.deleteEntreprise(id),
      equipes: this.api.deleteEquipe(id),
      projets: this.api.deleteProjet(id),
      details: this.api.deleteDetail(id),
    };
    this.mutate(requests[section], 'Record deleted.', () => {
      if (this.editing?.section === section && this.editing.id === id) {
        this.cancelEdit();
      }
    });
  }

  cancelEdit(): void {
    this.editing = null;
    this.entrepriseForm = { nom: '', adresse: '' };
    this.equipeForm = { nom: '', specialite: '', entrepriseId: null };
    this.projetForm = { sujet: '' };
    this.detailForm = { description: '', technologie: '', coutProvisoire: null, dateDebut: '' };
  }

  isEditing(section: Section): boolean {
    return this.editing?.section === section;
  }

  private mutate(request: Observable<unknown>, successMessage: string, afterSave: () => void): void {
    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';
    request.subscribe({
      next: () => {
        this.saving = false;
        this.successMessage = successMessage;
        afterSave();
        this.refreshAll();
      },
      error: (error: HttpErrorResponse) => {
        this.saving = false;
        this.showError('Saving changes', error);
      },
    });
  }

  private showError(action: string, error: HttpErrorResponse): void {
    this.errorMessage = error.status === 0
      ? `${action} failed. Check that the backend is available at http://localhost:30081.`
      : `${action} failed with HTTP ${error.status}.`;
  }
}
