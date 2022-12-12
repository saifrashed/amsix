import express from "express";
import {uploadProfilePictureService} from "../services/profile.service";

export async function uploadProfilePictureController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    const result = await uploadProfilePictureService(req, res, res.locals.jwt);

    if (result.error) return res.status(400).send(result.error);
    if (result.profilePicture) return res.status(200).send(result.profilePicture);
}


