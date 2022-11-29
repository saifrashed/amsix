import {prisma} from "../index";
import cloudinary from 'cloudinary'

const { CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET } =
    process.env

cloudinary.v2.config({
    cloud_name: CLOUDINARY_CLOUD_NAME,
    api_key: CLOUDINARY_API_KEY,
    api_secret: CLOUDINARY_API_SECRET,
    secure: true,
})


export async function uploadItemService(body: {
    filename: string,
    mimetype: string,
    dataURI: string,
    datapodId: number
}): Promise<{ item?: {}; error?: string }> {
    try {


        const uploadedFile = await cloudinary.v2.uploader.upload(body.dataURI, {
                overwrite: true,
                invalidate: true,
            },
            function (error, result) {
                return {item: {}, error: "Can't upload item"};
            });

        const uploadedItem = await prisma.item.create({
            data: {
                filename: body.filename,
                mimetype: body.mimetype,
                storageService: "Cloudinary",
                fileId: uploadedFile.public_id,
                fileUrl: uploadedFile.secure_url,
                datapodId: body.datapodId
            }
        });

        return {item: uploadedItem};
    } catch (error) {
        console.log(error);
        return {error: "Error during upload"};
    }
}

export async function deleteItemService(id: number): Promise<{ item?: {}; error?: string }> {
    try {

        const itemToDelete = await prisma.item.findUnique({
            where: {
                id: id
            }
        })

        if (!itemToDelete) return {item: {}, error: "Can't delete item because it doesn't exist"};

        const cloudinaryId = itemToDelete.fileId

        const cloudinaryDeleteResponse = await cloudinary.v2.uploader.destroy(cloudinaryId);

        if(cloudinaryDeleteResponse.result != "ok")  return {item: {}, error: "Can't delete item"};

        const deletedItem = await prisma.item.delete({
            where: {
                id: id,
            }
        })

        if (!deletedItem) return {item: {}, error: "Can't delete item"};

        return {item: deletedItem};

    } catch (error) {
        console.log(error);
        return {error: "Error during upload"};
    }
}
