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

