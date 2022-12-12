import {prisma} from "../index";
import * as dotenv from "dotenv";
import {Payload} from "../middleware/authentication.middleware";
import {v2 as cloudinary} from "cloudinary";

cloudinary.config({
    cloud_name: process.env.CLOUDINARY_CLOUD_NAME,
    api_key: process.env.CLOUDINARY_API_KEY,
    api_secret: process.env.CLOUDINARY_API_SECRET,
});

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

export async function editUserService(
    body: {
        firstName: string;
        lastName: string;
        displayName: string;
        zip: string;
        city: string;
        state: string;
    },
    jtwPayload: Payload
): Promise<{ user?: {}; error?: string }> {
    try {
        console.log("Editing user...");

        const editedUser = await prisma.user.update({
            where: {
                email: jtwPayload.email,
            },
            data: {
                firstName: body.firstName,
                lastName: body.lastName,
                displayName: body.displayName,
                zip: body.zip,
                city: body.city,
                state: body.state,
            },
        });

        return {user: editedUser};
    } catch (error) {
        console.log(error);
        return {error: "Error in updateUser"};
    }
}