export const TYPES: Record<string, string> = {
  REVISION_PERSONNELLE: 'Révision personnelle',
  TACHE_PERSONNELLE: 'Tâche personnelle',
  REUNION: 'Réunion',
  FORMATION_GROUPE: 'Formation de groupe',
};

export const ROLES: Record<string, string> = {
  CLIENT: 'Client',
  GERANT: 'Gérant',
  AGENT_SUIVI: 'Agent de suivi',
  AGENT_PAIEMENT: 'Agent de paiement',
};

/** Message d'erreur lisible à partir d'une réponse HTTP. */
export const message = (e: any): string =>
  e?.error?.message ?? (e?.status === 0 ? 'Le serveur ne répond pas. Vérifiez que le back-end est démarré.' : 'Une erreur est survenue.');

export const heure = (h: string): string => h.slice(0, 5);

export const dateLongue = (iso: string): string =>
  iso ? new Date(iso + 'T00:00:00').toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }) : '';

export const dt = (v: number | string | null | undefined): string =>
  v == null ? 'non défini' : `${Number(v).toLocaleString('fr-FR', { maximumFractionDigits: 3 })} DT`;

/** Date du jour au format AAAA-MM-JJ, à l'heure locale. */
export const aujourdhui = (): string => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};
