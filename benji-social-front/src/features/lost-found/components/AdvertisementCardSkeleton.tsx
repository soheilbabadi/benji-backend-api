import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Box from "@mui/material/Box";
import Skeleton from "@mui/material/Skeleton";

interface AdvertisementCardSkeletonProps {
  count?: number;
}

/** Loading placeholder matching AdvertisementCard's dimensions. */
export default function AdvertisementCardSkeleton({ count = 1 }: AdvertisementCardSkeletonProps) {
  return (
    <>
      {Array.from({ length: count }).map((_, index) => (
        <Card
          key={index}
          elevation={0}
          sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}
        >
          <Skeleton variant="rectangular" height={200} />
          <CardContent sx={{ p: 2.5 }}>
            <Box sx={{ display: "flex", gap: 1, mb: 1.5 }}>
              <Skeleton variant="rounded" width={64} height={24} />
              <Skeleton variant="rounded" width={70} height={24} />
            </Box>
            <Skeleton variant="text" sx={{ fontSize: "1.1rem", width: "70%" }} />
            <Skeleton variant="text" width="90%" />
            <Skeleton variant="text" width="60%" />
            <Skeleton variant="text" width="40%" />
          </CardContent>
        </Card>
      ))}
    </>
  );
}
