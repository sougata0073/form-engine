import { FormAccessorRole } from '../../type/form-accessor-role';

export interface FormAccessor {
  userId: string | null;
  userName: string;
  email: string;
  avatarUrl: string | null;
  role: FormAccessorRole;
}
