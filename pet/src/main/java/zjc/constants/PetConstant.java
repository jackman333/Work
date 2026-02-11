package zjc.constants;

import lombok.Getter;

@Getter
public enum PetConstant {
    PET_ADD_SUCCESS("宠物添加成功"),
    PET_ADD_FAIL( "宠物添加失败"),
    PET_UPDATE_SUCCESS("宠物更新成功"),
    PET_UPDATE_FAIL("宠物更新失败"),
    PET_DELETE_SUCCESS( "宠物删除成功"),
    PET_DELETE_FAIL("宠物删除失败");

    private final String msg;
    PetConstant(String msg) {
         this.msg = msg;
    }
}
