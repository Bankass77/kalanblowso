import { Directive, Input, TemplateRef, ViewContainerRef, inject } from '@angular/core';
import { RoleService } from '../core/role.service';

@Directive({
  selector: '[appCan]',
  standalone: true,
})
export class AppCanDirective {
  private readonly viewContainer = inject(ViewContainerRef);
  private readonly templateRef = inject(TemplateRef);
  private readonly roleService = inject(RoleService);

  @Input()
  set appCan(permission: string) {
    const hasPermission = this.roleService.hasPermission(
      this.roleService.currentRole,
      permission
    );
    if (hasPermission) {
      this.viewContainer.createEmbeddedView(this.templateRef);
    } else {
      this.viewContainer.clear();
    }
  }
}
