import { AbstractControl, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

export class CommonValidators {
  static emailArray: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
    const EMAIL_REGEXP =
      /^(?=.{1,254}$)(?=.{1,64}@)[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+(?:\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+)*@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$/;

    const emails: string[] = control.value;

    if (emails.some((email) => !EMAIL_REGEXP.test(email))) {
      return { emailArray: true };
    }

    return null;
  };
}
