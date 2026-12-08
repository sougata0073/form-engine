import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { MatDialogRef, MatDialogTitle, MatDialogContent } from '@angular/material/dialog';
import { EditFormService } from '../../service/edit-form-service';
import { EditFormStateService } from '../../service/edit-form-state-service';
import { PublishFormDialog } from '../publish-form-dialog/publish-form-dialog';
import { MatIcon, MatIconModule } from '@angular/material/icon';
import { MatIconButton, MatButton, MatButtonModule } from '@angular/material/button';
import { MatTooltip } from '@angular/material/tooltip';
import {
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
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
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { Clipboard } from '@angular/cdk/clipboard';
import { FormAccessorAddReq } from '../../model/form/form-accessors-add-req';
import { FormAccessorUpdateReq } from '../../model/form/form-accessor-update-req';
import { CommonValidators } from '../../formValidator/common-validators';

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
  protected clipboard = inject(Clipboard);
  protected snackbar = inject(MatSnackBar);
  protected router = inject(Router);

  protected formInfo = this.editFormService.formInfo;
  protected ownUserId = this.authService.getJwtData()?.sub;

  protected formAccessors = signal<(FormAccessor & { toBeRemoved: boolean })[]>([]);

  protected formEditAccess = signal<FormGeneralAccess | null>(null);
  protected formRespondAccess = signal<FormGeneralAccess | null>(null);
  protected hasPendingAccessRemoval = computed(() => {
    return this.formAccessors().some((acc) => acc.toBeRemoved);
  });

  protected formGroup = new FormGroup({
    accessors: new FormControl<string[]>([], {
      nonNullable: true,
      validators: [CommonValidators.emailArray],
    }),
    accessorRole: new FormControl<FormAccessorRole>('RESPONDER', { nonNullable: true }),
    notifyAccessor: new FormControl<boolean>(true, { nonNullable: true }),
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
            return [...prev, ...res.accessors.map((acc) => ({ ...acc, toBeRemoved: false }))];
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

      if (prevAccessors.includes(value)) {
        event.chipInput!.clear();
        return;
      }

      const emails = value.split(',').map((val) => val.trim());

      this.formGroup.controls.accessors.setValue([...prevAccessors, ...emails]);
    }

    event.chipInput!.clear();
  }

  protected removeAddedAccessor(accessor: string) {
    var filteredAccessors = this.formGroup
      .getRawValue()
      .accessors.filter((acc) => acc !== accessor);
    this.formGroup.controls.accessors.setValue(filteredAccessors);
  }

  protected onAddFormAccessorsClick() {
    const accessors: FormAccessorAddReq[] = this.formGroup.getRawValue().accessors.map((acc) => ({
      email: acc,
      role: this.formGroup.getRawValue().accessorRole,
    }));

    const notifyPeople = this.formGroup.getRawValue().notifyAccessor;

    this.editFormService.addFormAccessors(
      {
        notifyPeople: notifyPeople,
        notifyPeopleMessage: notifyPeople ? this.formGroup.getRawValue().notifyMessage : null,
        accessors: accessors,
      },
      () => {
        this.formGroup.patchValue({
          accessors: [],
          accessorRole: 'RESPONDER',
        });
        this.formAccessors.set([]);

        this.hasMoreItemsFormAccessors = true;
        this.pageNumberFormAccessors = 0;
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
                return [...prev, ...res.accessors.map((acc) => ({ ...acc, toBeRemoved: false }))];
              });
            } else {
              this.hasMoreItemsFormAccessors = false;
            }
          },
        );
      },
    );
  }

  protected onUserFormAccessChange(email: string, access: FormAccessorRole) {
    this.formAccessors.update((prev) =>
      prev.map((acc) => (acc.email === email ? { ...acc, toBeRemoved: false } : { ...acc })),
    );

    this.editFormService.updateFormAccessor(
      email,
      {
        accessorRole: access,
        updateFields: ['accessorRole' satisfies keyof FormAccessorUpdateReq],
      },
      () => {
        this.formAccessors.update((prev) => {
          return prev.map((acc) => (acc.email === email ? { ...acc, role: access } : { ...acc }));
        });
      },
    );
  }

  protected onUserTransferOwnershipClick(email: string) {
    this.editFormService.transferFormOwnership(
      {
        newOwnerEmail: email,
      },
      () => {
        this.formAccessors.update((prev) =>
          prev.map((acc) => {
            if (acc.userId === this.ownUserId) {
              return { ...acc, role: 'EDITOR' };
            } else if (acc.email === email) {
              return { ...acc, role: 'OWNER' };
            }

            return { ...acc };
          }),
        );
      },
    );
  }

  protected onUserRemoveAccessClick(email: string) {
    this.formAccessors.update((prev) =>
      prev.map((acc) => (acc.email === email ? { ...acc, toBeRemoved: true } : { ...acc })),
    );
  }

  protected onEditAccessChange(access: FormGeneralAccess) {
    if (access === 'ANYONE') {
      this.formRespondAccess.set('ANYONE');
    }

    this.formEditAccess.set(access);
  }

  protected onRespondAccessChange(access: FormGeneralAccess) {
    this.formRespondAccess.set(access);
  }

  protected onSaveOrDoneClick() {
    if (!this.hasPendingAccessRemoval()) {
      this.dialogRef.close();
      return;
    }

    this.editFormService.removeFormAccessors(
      {
        accessorEmails: this.formAccessors()
          .filter((acc) => acc.toBeRemoved)
          .map((acc) => acc.email),
      },
      () => {
        this.formAccessors.update((prev) => prev.filter((acc) => !acc.toBeRemoved));
        this.dialogRef.close();
      },
    );
  }

  protected onCopyResponderLinkClick() {
    const relativeUrl = this.router.serializeUrl(
      this.router.createUrlTree(['forms', this.formInfo()?.id, 'view']),
    );
    const link = `${window.location.origin}${relativeUrl}`;

    this.clipboard.copy(link);

    this.snackbar
      .open('Copied to clipboard', undefined, {
        horizontalPosition: 'start',
        verticalPosition: 'bottom',
      })
      ._dismissAfter(2000);
  }

  protected formatFormAccessorRole(str?: string) {
    return (str?.at(0)?.toUpperCase() ?? '') + (str?.substring(1).toLowerCase() ?? '');
  }
}
