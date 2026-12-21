package org.types;
import org.joml.Vector2i;
public class AABB {
    public Vector2i min;
    public Vector2i max;

    public AABB(Vector2i min, Vector2i max){
        this.min = new Vector2i(min);
        this.max = new Vector2i(max);
    }

    public AABB(Vector2i origin, int w, int h){
        this.min = origin;
        this.max = new Vector2i(
                origin.x + w,
                origin.y + h
        );
    }

    public boolean intersects(AABB aabb){
        return min.x <= aabb.max.x && max.x >= aabb.min.x && min.y <= aabb.max.y && max.y >= aabb.min.y;
    }

    public AABB intersectional_area(AABB aabb){
        if (!(min.x <= aabb.max.x && max.x >= aabb.min.x && min.y <= aabb.max.y && max.y >= aabb.min.y)) {
            return null;
        }

        Vector2i overlap_min = new Vector2i(
                Math.max(min.x, aabb.min.x),
                Math.max(min.y, aabb.min.y)
        );
        Vector2i overlap_max = new Vector2i(
                Math.min(max.x, aabb.max.x),
                Math.min(max.y, aabb.max.y)
        );

        return new AABB(overlap_min, overlap_max);
    }
}
