import express from "express";
import {uploadItemService} from "../services/item.service";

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

export async function readAllItemsController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {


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


    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}