import { Permission } from "@api/models";

// Một mã hoặc cùng mã (any-of) - dùng cho route data, menu
export type PermissionRequirement = Permission | readonly Permission[];

// Không khai -> mảng rỗng
export function permissionsOf(requirement?: PermissionRequirement): readonly Permission[] {
    if (requirement === undefined) {
        return [];
    }
    return typeof requirement === 'string' ? [requirement] : requirement;
}