import java.util.List;

import static jdk.jpackage.internal.WixAppImageFragmentBuilder.Id.Folder;

interface MultiFolder extends Folder {
    List<Folder> getFolders();
}