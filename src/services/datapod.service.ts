import {prisma} from "../index";
import * as dotenv from "dotenv";

dotenv.config();


export async function createDatapodService(body: {
    title: string,
    description: string,
    created_at: Date,
    updated_at: Date,
    userId: number
}): Promise<{ datapod?: {}; error?: string }> {
    try {

        // create datapod
        const datapod = await prisma.datapod.create({
            data: {
                title: body.title,
                description: body.description,
                created_at: body.created_at,
                updated_at: body.updated_at,
                userId: body.userId
            }
        });


        return {datapod: datapod};
    } catch (error) {
        console.log(error);
        return {error: "Error in createDatapod"};
    }
}

export async function readDatapodService(id: number): Promise<{ datapod?: {}; error?: string }> {
    try {

        const foundDatapod = await prisma.datapod.findUnique({
            where: {
                id: id,
            }
        })

        if (!foundDatapod) return {error: "Can't find datapod"};

        return {datapod: foundDatapod};
    } catch (error) {
        console.log(error);
        return {error: "Error in updateDatapod"};
    }
}

export async function updateDatapodService(body: {
    id: number,
    title: string,
    description: string,
    updated_at: Date,
    userId: number
}): Promise<{ datapod?: {}; error?: string }> {
    try {

        const updatedDatapod = await prisma.datapod.update({
            where: {
                id: body.id,
            },
            data: {
                title: body.title,
                description: body.description,
                updated_at: body.updated_at,
                userId: body.userId
            },
        })


        return {datapod: updatedDatapod};
    } catch (error) {
        console.log(error);
        return {error: "Error in updateDatapod"};
    }
}


export async function deleteDatapodService(id: number): Promise<{ datapod?: {}; error?: string }> {
    try {

        const deletedDatapod = await prisma.datapod.delete({
            where: {
                id: id,
            }
        })

        if (!deletedDatapod) return {error: "Can't delete datapod because it doesn't exist"};

        return {datapod: deletedDatapod};
    } catch (error) {
        console.log(error);
        return {error: "Error in updateDatapod"};
    }
}

