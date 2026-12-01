export type Role = 'KLANT' | 'MEDEWERKER' | 'CHAUFFEUR';

export const ROLES: readonly Role[] = ['KLANT', 'MEDEWERKER', 'CHAUFFEUR'];

/** Human-readable label per role, for the UI. */
export const ROLE_LABELS: Record<Role, string> = {
  KLANT: 'Klant',
  MEDEWERKER: 'Medewerker',
  CHAUFFEUR: 'Chauffeur'
};

export interface User {
  username: string;
  role: Role;
}
