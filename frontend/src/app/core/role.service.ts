import { Injectable } from '@angular/core';
import { RoleConfig, ROLE_CONFIGS } from './role-config';

@Injectable({ providedIn: 'root' })
export class RoleService {
  currentRole: string | null = null;

  setRole(role: string | null): void {
    this.currentRole = role;
  }

  getConfig(role: string | null | undefined): RoleConfig | null {
    if (!role) {
      return null;
    }
    return ROLE_CONFIGS[role] ?? null;
  }

  hasPermission(role: string | null | undefined, permission: string): boolean {
    const config = this.getConfig(role);
    return config ? config.permissions.includes(permission) : false;
  }

  hasAnyRole(role: string | null | undefined, allowedRoles: string[]): boolean {
    return !!role && allowedRoles.includes(role);
  }
}
