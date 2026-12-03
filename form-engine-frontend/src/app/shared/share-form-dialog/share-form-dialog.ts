import { Component, inject, OnInit, signal } from '@angular/core';
import { MatDialogRef, MatDialogTitle, MatDialogContent } from '@angular/material/dialog';
import { EditFormService } from '../../service/edit-form-service';
import { EditFormStateService } from '../../service/edit-form-state-service';
import { PublishFormDialog } from '../publish-form-dialog/publish-form-dialog';
import { MatIcon, MatIconModule } from '@angular/material/icon';
import { MatIconButton, MatButton, MatButtonModule } from '@angular/material/button';
import { MatTooltip } from '@angular/material/tooltip';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatChipInputEvent, MatChipsModule } from '@angular/material/chips';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { FormAccessorRole } from '../../type/form-accessor-role';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { UserSummary } from '../../model/user/user-summary';
import { AuthService } from '../../service/auth-service';
import { FormAccessor } from '../../model/user/form-accessor';
import { InfiniteScrollList } from '../infinite-scroll-list/infinite-scroll-list';
import { camelCase } from 'lodash';
import { MatMenu, MatMenuItem, MatMenuTrigger } from '@angular/material/menu';
import { MatDivider } from '@angular/material/divider';

type FormGeneralAccess = 'RESTRICTED' | 'ANYONE';

@Component({
  selector: 'app-share-form-dialog',
  imports: [
    MatDialogTitle,
    MatIconModule,
    MatIcon,
    MatIconButton,
    MatTooltip,
    MatDialogContent,
    MatButtonModule,
    MatFormFieldModule,
    MatChipsModule,
    FormsModule,
    ReactiveFormsModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    InfiniteScrollList,
    MatMenu,
    MatMenuTrigger,
    MatMenuItem,
    MatDivider,
  ],
  templateUrl: './share-form-dialog.html',
  styleUrl: './share-form-dialog.scss',
})
export class ShareFormDialog implements OnInit {
  protected editFormService = inject(EditFormService);
  protected editFormStateService = inject(EditFormStateService);
  protected authService = inject(AuthService);
  protected dialogRef = inject(MatDialogRef<ShareFormDialog>);

  protected formInfo = this.editFormService.formInfo;
  protected ownUserId = this.authService.getJwtData()?.sub;

  protected formAccessors = signal<FormAccessor[]>([]);

  protected formEditAccess = signal<FormGeneralAccess | null>(null);
  protected formRespondAccess = signal<FormGeneralAccess | null>(null);

  protected formGroup = new FormGroup({
    accessors: new FormControl<string[]>([], { nonNullable: true }),
    accessorRole: new FormControl<FormAccessorRole>('RESPONDER', { nonNullable: true }),
    notifyAccessor: new FormControl<boolean>(false, { nonNullable: true }),
    notifyMessage: new FormControl<string | null>(null),
  });

  protected isNextPageLoadingFormAccessors = signal<boolean>(false);
  protected hasMoreItemsFormAccessors: boolean = true;
  protected pageNumberFormAccessors: number = 0;
  protected readonly pageSizeFormAccessors: number = 20;

  ngOnInit(): void {
    this.formEditAccess.set(
      this.formInfo()?.generalSettings.canAnyoneEdit ? 'ANYONE' : 'RESTRICTED',
    );

    this.formRespondAccess.set(
      this.formInfo()?.generalSettings.canAnyoneRespond ? 'ANYONE' : 'RESTRICTED',
    );
  }

  protected loadNextPageFormAccessors() {
    if (this.isNextPageLoadingFormAccessors() || !this.hasMoreItemsFormAccessors) return;

    this.isNextPageLoadingFormAccessors.set(true);

    this.editFormService.getFormAccessors(
      this.pageNumberFormAccessors,
      this.pageSizeFormAccessors,
      (res) => {
        this.isNextPageLoadingFormAccessors.set(false);

        if (res.accessors.length) {
          this.pageNumberFormAccessors++;

          if (res.accessors.length < this.pageSizeFormAccessors) {
            this.hasMoreItemsFormAccessors = false;
          }

          this.formAccessors.update((prev) => {
            return [...prev, ...res.accessors];
          });
        } else {
          this.hasMoreItemsFormAccessors = false;
        }
      },
    );
  }

  protected addAccessor(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();

    if (value) {
      const prevAccessors = this.formGroup.getRawValue().accessors;
      this.formGroup.controls.accessors.setValue([...prevAccessors, value]);
    }

    event.chipInput!.clear();
  }

  protected removeAddedAccessor(accessor: string) {
    var filteredAccessors = this.formGroup
      .getRawValue()
      .accessors.filter((acc) => acc !== accessor);
    this.formGroup.controls.accessors.setValue(filteredAccessors);
  }

  protected onUserFormAccessChange(userId: string, access: FormAccessorRole) {
    
  }

  protected onUserTransferOwnershipClick(userId: string) {}

  protected onUserRemoveAccessClick(userId: string) {}

  protected onEditAccessChange(access: FormGeneralAccess) {
    if (access === 'ANYONE') {
      this.formRespondAccess.set('ANYONE');
    }

    this.formEditAccess.set(access);
  }

  protected onRespondAccessChange(access: FormGeneralAccess) {
    this.formRespondAccess.set(access);
  }

  protected formatFormAccessorRole(str?: string) {
    return (str?.at(0)?.toUpperCase() ?? '') + (str?.substring(1).toLowerCase() ?? '');
  }
}
