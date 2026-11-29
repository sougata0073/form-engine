import { FormAccessorRole } from "../../type/form-accessor-role";
import { UserSummary } from "./user-summary";

export interface FormAccessor extends UserSummary {
    role: FormAccessorRole
}