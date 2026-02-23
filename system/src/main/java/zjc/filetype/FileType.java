package zjc.filetype;

import java.util.Arrays;
import java.util.List;

public class FileType {
    // 允许的文件类型
    public static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp"
    );
    public static final List<String> ALLOWED_DOC_TYPES = Arrays.asList(
            "pdf", "doc", "docx", "dicom", "dcm"  // 包含医学影像格式
    );
}
