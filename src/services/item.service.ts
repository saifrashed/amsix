import {prisma} from "../index";

export async function uploadItemService(body: {
    filename: string,
    mimetype: string,
    storageService: string,
    serviceId: number,
    datapodId: number
}): Promise<{ item?: {}; error?: string }> {
    try {

        const uploadedItem = await prisma.item.create({
            data: {
                filename: body.filename,
                mimetype: body.mimetype,
                storageService: body.storageService,
                serviceId: body.serviceId,
                datapodId: body.datapodId,
            }
        });

        return {item: uploadedItem};
    } catch (error) {
        console.log(error);
        return {error: "Error during upload"};
    }
}

