import { prisma } from "../index";
import * as dotenv from "dotenv";

dotenv.config();

export async function createPermissionService(body: {
  name: string;
  description: string;
}): Promise<{ permission?: {}; error?: string }> {
  try {
    // create permission
    const permission = await prisma.permission.create({
      data: {
        name: body.name,
        description: body.description,
      },
    });

    return { permission: permission };
  } catch (error) {
    console.log(error);
    return { error: "Error in createPermission" };
  }
}

export async function getPermissionService({
  name,
}: {
  name: string;
}): Promise<{ permission?: {}; error?: string }> {
  console.log(name);
  try {
    const foundPermission = await prisma.permission.findUnique({
      where: {
        name: name,
      },
    });

    if (!foundPermission)
      return { permission: {}, error: "Can't find permission" };

    return { permission: foundPermission };
  } catch (error) {
    console.log(error);
    return { error: "Error in readPermission" };
  }
}
