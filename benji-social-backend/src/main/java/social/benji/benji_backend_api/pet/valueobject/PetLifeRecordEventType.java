package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

@Getter
public enum PetLifeRecordEventType {
    BIRTH_JOINING_FAMILY("تولد و پیوستن به خانواده"),
    VACCINATION_PREVENTIVE_CARE("واکسیناسیون و مراقبت پیشگیرانه"),
    VETERINARY_VISIT("مراجعه به دامپزشک"),
    MEDICATION("دارو"),
    WEIGHT("وزن"),
    NUTRITION_DIET_CHANGE("تغییر تغذیه و رژیم غذایی"),
    GROOMING_HYGIENE("آراستگی و بهداشت"),
    ACTIVITY("فعالیت"),
    OTHER("سایر");

    private final String value;

    PetLifeRecordEventType(String value) {
        this.value = value;
    }

    public static PetLifeRecordEventType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PetLifeRecordEventType item : PetLifeRecordEventType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
