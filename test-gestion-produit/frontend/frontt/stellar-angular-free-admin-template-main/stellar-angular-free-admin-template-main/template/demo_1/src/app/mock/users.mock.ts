export type BackOfficeRole = 'admin' | 'ops' | 'support' | 'finance';

export interface BackOfficeUser {
  id: string;
  name: string;
  email: string;
  role: BackOfficeRole;
  lastLoginAt: string;
  active: boolean;
  department: string;
}

export const MOCK_USERS: BackOfficeUser[] = [
  {
    id: 'usr-ops-1',
    name: 'Camille Rousseau',
    email: 'c.rousseau@flashdrop.io',
    role: 'admin',
    lastLoginAt: '2026-04-03T08:30:00Z',
    active: true,
    department: 'Direction ops',
  },
  {
    id: 'usr-supp-2',
    name: 'Julien Morel',
    email: 'j.morel@flashdrop.io',
    role: 'support',
    lastLoginAt: '2026-04-02T17:12:00Z',
    active: true,
    department: 'Support client',
  },
  {
    id: 'usr-log-3',
    name: 'Amira Ben Salem',
    email: 'a.bensalem@flashdrop.io',
    role: 'ops',
    lastLoginAt: '2026-03-28T11:00:00Z',
    active: false,
    department: 'Logistique Sud',
  },
  {
    id: 'usr-fin-4',
    name: 'Thomas Verdier',
    email: 't.verdier@flashdrop.io',
    role: 'finance',
    lastLoginAt: '2026-04-03T07:45:00Z',
    active: true,
    department: 'Finance',
  },
  {
    id: 'usr-supp-5',
    name: 'Léa Fontaine',
    email: 'l.fontaine@flashdrop.io',
    role: 'support',
    lastLoginAt: '2026-04-01T15:20:00Z',
    active: true,
    department: 'Support N2',
  },
];
