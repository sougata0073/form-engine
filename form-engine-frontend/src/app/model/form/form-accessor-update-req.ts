import { FormAccessorRole } from '../../type/form-accessor-role';
import { PatchReq } from '../common/patch-req';

export interface FormAccessorUpdateReq extends PatchReq {
  accessorRole: FormAccessorRole;
}
