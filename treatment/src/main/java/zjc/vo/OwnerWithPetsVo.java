package zjc.vo;

import lombok.Data;
import java.util.List;

@Data
public class OwnerWithPetsVo {
    private Long ownerId;
    private String ownerName;
    private List<PetInfo> pets;

    @Data
    public static class PetInfo {
        private Long petId;
        private String petName;
    }
}
