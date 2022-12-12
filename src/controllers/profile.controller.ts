import express from "express";
import {editUserService, uploadProfilePictureService} from "../services/profile.service";
import {getUserService} from "../services/authentication.service";

export async function uploadProfilePictureController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    const result = await uploadProfilePictureService(req, res, res.locals.jwt);

    if (result.error) return res.status(400).send(result.error);
    if (result.profilePicture) return res.status(200).send(result.profilePicture);
}

export async function editUserController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    const result = await getUserService(res.locals.jwt);

    try {
        const updatedUser = await editUserService(req.body, res.locals.jwt);
        res.status(200).send(updatedUser);
    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}



