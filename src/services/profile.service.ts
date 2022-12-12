import {prisma} from "../index";
import * as dotenv from "dotenv";
import {Payload} from "../middleware/authentication.middleware";
import {v2 as cloudinary} from "cloudinary";

const jwt = require("jsonwebtoken");
dotenv.config();

export async function uploadProfilePictureService(
    req: any,
    res: any,
    jtwPayload: Payload
): Promise<{ profilePicture?: {}; error?: string }> {
    try {
        const uploadedFile = await cloudinary.uploader.upload(
            req.file.path,
            {
                overwrite: true,
                invalidate: true,
            },
            function (error: any, result: any) {
                return {profilePicture: {}, error: "Can't upload item"};
            }
        );

        const uploadedProfilePicture = await prisma.user.update({
            where: {
                email: jtwPayload.email,
            },
            data: {
                profilePicture: uploadedFile.secure_url,
            },
        });

        return {profilePicture: uploadedProfilePicture};
    } catch (error) {
        console.log(error);
        return {error: "Error during upload"};
    }
}