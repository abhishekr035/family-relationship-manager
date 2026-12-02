
package com.familymanager.modules.kinship.rules;

import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.kinship.enums.KinshipType;

public final class KinshipRules {

    private KinshipRules() {
    }

    public static KinshipType parentType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.FATHER;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.MOTHER;
        }
        return null;
    }

    public static KinshipType childType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.SON;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.DAUGHTER;
        }
        return null;
    }

    public static KinshipType siblingType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.BROTHER;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.SISTER;
        }
        return null;
    }

    public static KinshipType grandparentType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.GRANDFATHER;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.GRANDMOTHER;
        }
        return null;
    }

    public static KinshipType grandchildType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.GRANDSON;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.GRANDDAUGHTER;
        }
        return null;
    }

    public static KinshipType auntOrUncleType(
            Gender memberGender,
            Gender parentGender
    ) {
        if (parentGender == Gender.MALE) {
            if (memberGender == Gender.MALE) {
                return KinshipType.PATERNAL_UNCLE;
            }
            if (memberGender == Gender.FEMALE) {
                return KinshipType.PATERNAL_AUNT;
            }
        }

        if (parentGender == Gender.FEMALE) {
            if (memberGender == Gender.MALE) {
                return KinshipType.MATERNAL_UNCLE;
            }
            if (memberGender == Gender.FEMALE) {
                return KinshipType.MATERNAL_AUNT;
            }
        }

        return null;
    }

    public static KinshipType nieceOrNephewType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.NEPHEW;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.NIECE;
        }
        return null;
    }

    public static KinshipType spouseType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.HUSBAND;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.WIFE;
        }
        return KinshipType.SPOUSE;
    }

    public static KinshipType parentInLawType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.FATHER_IN_LAW;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.MOTHER_IN_LAW;
        }
        return null;
    }


    public static KinshipType stepParentType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.STEP_FATHER;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.STEP_MOTHER;
        }
        return null;
    }

    public static KinshipType stepChildType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.STEP_SON;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.STEP_DAUGHTER;
        }
        return null;
    }

    public static KinshipType stepSiblingType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.STEP_BROTHER;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.STEP_SISTER;
        }
        return null;
    }

    public static KinshipType siblingInLawType(Gender gender) {
        if (gender == Gender.MALE) {
            return KinshipType.BROTHER_IN_LAW;
        }
        if (gender == Gender.FEMALE) {
            return KinshipType.SISTER_IN_LAW;
        }
        return null;
    }
}
