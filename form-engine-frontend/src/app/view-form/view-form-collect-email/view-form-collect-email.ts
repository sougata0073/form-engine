import {
  Component,
  inject,
  input,
  OnChanges,
  OnInit,
  output,
  signal,
  SimpleChanges,
} from '@angular/core';
import { QuestionCard } from '../../shared/question-card/question-card';
import { FormDetails } from '../../model/form/form-details';
import { AuthService } from '../../service/auth-service';
import { MatCheckbox } from '@angular/material/checkbox';
import { MatError, MatFormField, MatFormFieldModule, MatLabel } from '@angular/material/form-field';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatInput } from '@angular/material/input';
import { ViewFormStateService } from '../../service/view-form-state-service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-view-form-collect-email',
  imports: [
    QuestionCard,
    MatCheckbox,
    MatFormFieldModule,
    ReactiveFormsModule,
    MatError,
    MatFormField,
    MatInput,
    MatLabel,
  ],
  templateUrl: './view-form-collect-email.html',
  styleUrl: './view-form-collect-email.scss',
})
export class ViewFormCollectEmail implements OnInit, OnChanges {
  formRes = input.required<FormDetails>();
  submitClick = input.required<Observable<boolean>>();
  clearClick = input.required<Observable<boolean>>();

  email = output<string>();

  private questionId = crypto.randomUUID();

  protected authService = inject(AuthService);
  private viewFormStateService = inject(ViewFormStateService);

  hasError = signal<boolean>(false);

  protected formGroup = new FormGroup({
    email: new FormControl<string | null>(null, {
      nonNullable: true,
      validators: [Validators.email],
    }),
    verifiedEmailConfirmation: new FormControl<boolean | null>(null, {
      nonNullable: true,
    }),
  });

  ngOnInit(): void {
    this.initialize();

    this.submitClick().subscribe(() => {
      const email = this.formGroup.getRawValue().email;

      if (email !== null) {
        this.email.emit(email);
      }
    });

    this.clearClick().subscribe(() => {
      this.formGroup.patchValue({
        email: null,
        verifiedEmailConfirmation: null,
      });
    });

    this.formGroup.controls.email.valueChanges.subscribe(() => {
      this.hasError.set(
        this.formGroup.controls.email.touched && this.formGroup.controls.email.invalid,
      );
    });

    this.viewFormStateService.setFormSubmitCallback(this.questionId, this.formSubmitCallback);
  }

  ngOnChanges(changes: SimpleChanges): void {
    const formResChange = changes['formRes'];
    if (!formResChange.isFirstChange()) {
      this.initialize();
      this.viewFormStateService.setFormSubmitCallback(this.questionId, this.formSubmitCallback);
    }
  }

  private initialize() {
    const emailCollectionOption = this.formRes().formInfo.responseSettings.emailCollectionOption;

    if (emailCollectionOption === 'RESPONDER_INPUT') {
      this.formGroup.controls.email.addValidators(Validators.required);
    } else if (emailCollectionOption === 'VERIFIED') {
      this.formGroup.controls.verifiedEmailConfirmation.addValidators(Validators.required);
    }
  }

  protected formSubmitCallback = () => {
    const emailConfirmation = this.formGroup.getRawValue().verifiedEmailConfirmation;

    if (!emailConfirmation) {
      this.formGroup.controls.verifiedEmailConfirmation.setErrors({
        required: true,
      });
    }

    this.viewFormStateService.putToQuestionErrorMap(this.questionId, this.formGroup.invalid);
    this.formGroup.markAllAsTouched();
    this.hasError.set(this.formGroup.invalid);
  };
}
