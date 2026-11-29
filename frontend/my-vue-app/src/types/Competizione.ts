import type { Area } from './Area'

export interface Competizione {
    id: number, 
    name: string, 
    code: string, 
    type: string, 
    emblem: string,
    area?: Area
}
