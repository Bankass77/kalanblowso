import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { RoleService } from './role.service';

export const roleGuard: CanActivateFn = (route, state) => {
  const roleService = inject(RoleService);
  const router = inject(Router);

  const allowedRoles = route.data?.['roles'] as string[] | undefined;
  const userRole = roleService.currentRole;

  if (!userRole || (allowedRoles && !allowedRoles.includes(userRole))) {
    router.navigateByUrl('/unauthorized');
    return false;
  }
  return true;
};
