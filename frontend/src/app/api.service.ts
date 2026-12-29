import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Entreprise {
  id: number;
  nom: string;
  adresse: string;
}

export interface Equipe {
  id: number;
  nom: string;
  specialite: string;
  entreprise: Entreprise | null;
}

export interface Projet {
  id: number;
  sujet: string;
}

export interface ProjetDetaille {
  id: number;
  description: string;
  technologie: string;
  coutProvisoire: number | null;
  dateDebut: string | null;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:30081';

  getEntreprises(): Observable<Entreprise[]> {
    return this.http.get<Entreprise[]>(`${this.baseUrl}/entreprise/all`);
  }

  addEntreprise(payload: Omit<Entreprise, 'id'>): Observable<Entreprise> {
    return this.http.post<Entreprise>(`${this.baseUrl}/entreprise/add`, payload);
  }

  updateEntreprise(payload: Entreprise): Observable<Entreprise> {
    return this.http.put<Entreprise>(`${this.baseUrl}/entreprise/update`, payload);
  }

  deleteEntreprise(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/entreprise/delete/${id}`);
  }

  getEquipes(): Observable<Equipe[]> {
    return this.http.get<Equipe[]>(`${this.baseUrl}/equipe/all`);
  }

  addEquipe(payload: Omit<Equipe, 'id'>): Observable<Equipe> {
    return this.http.post<Equipe>(`${this.baseUrl}/equipe/add`, payload);
  }

  updateEquipe(payload: Equipe): Observable<Equipe> {
    return this.http.put<Equipe>(`${this.baseUrl}/equipe/update`, payload);
  }

  deleteEquipe(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/equipe/delete/${id}`);
  }

  getProjets(): Observable<Projet[]> {
    return this.http.get<Projet[]>(`${this.baseUrl}/projet/all`);
  }

  addProjet(payload: Omit<Projet, 'id'>): Observable<Projet> {
    return this.http.post<Projet>(`${this.baseUrl}/projet/add`, payload);
  }

  updateProjet(payload: Projet): Observable<Projet> {
    return this.http.put<Projet>(`${this.baseUrl}/projet/update`, payload);
  }

  deleteProjet(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/projet/delete/${id}`);
  }

  getDetails(): Observable<ProjetDetaille[]> {
    return this.http.get<ProjetDetaille[]>(`${this.baseUrl}/projet-detaille/all`);
  }

  addDetail(payload: Omit<ProjetDetaille, 'id'>): Observable<ProjetDetaille> {
    return this.http.post<ProjetDetaille>(`${this.baseUrl}/projet-detaille/add`, payload);
  }

  updateDetail(payload: ProjetDetaille): Observable<ProjetDetaille> {
    return this.http.put<ProjetDetaille>(`${this.baseUrl}/projet-detaille/update`, payload);
  }

  deleteDetail(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/projet-detaille/delete/${id}`);
  }
}
