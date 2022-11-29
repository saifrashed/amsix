import express from "express";
import {deleteItemService, uploadItemService} from "../services/item.service";

export async function uploadItemController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {

        const newItem = await uploadItemService(req.body)

        res.status(200).send(newItem);


    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}

export async function deleteItemController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {
        const deleteResponse = await deleteItemService(Number(req.params.id))

        res.status(200).send(deleteResponse);

    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}