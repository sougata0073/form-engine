import { FormAccessorRole } from '../../type/form-accessor-role';

export interface FormAccessorsAddReq {
  notifyPeople: boolean;
  notifyPeopleMessage: string | null;
  accessors: FormAccessorAddReq[];
}

export interface FormAccessorAddReq {
  email: string;
  role: FormAccessorRole;
}
