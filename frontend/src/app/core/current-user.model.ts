export interface ChildView {
  learnerId: string;
  matricule: string;
  actif: boolean;
}

export interface CurrentUser {
  accountId: string;
  login: string;
  role: string;
  children: ChildView[];
}
