"use client";

import { useRouter } from "next/navigation";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import PostForm from "@/features/blog/components/PostForm";
import { useBlogPost, useUpdateBlogPost } from "@/features/blog/hooks/use-blog-posts";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";
import type { UpdateBlogPostDto } from "@/features/blog/types/blog.types";

export default function EditPageClient({ id }: { id: string }) {
  const router = useRouter();
  const { showToast } = useToast();
  const { data: post, isLoading, isError } = useBlogPost(id);
  const updatePost = useUpdateBlogPost(id);

  if (isError) {
    return <Alert severity="error">مقاله یافت نشد یا در دسترس نیست.</Alert>;
  }

  const handleSubmit = (values: {
    title: string;
    content: string;
    tags?: string[];
    categories?: string[];
    blogPostStatus: UpdateBlogPostDto["blogPostStatus"];
  }) => {
    // UpdateBlogPostDto is a partial update: only the edited fields are sent,
    // so server-managed fields (attachments, author) are never overwritten.
    const dto: UpdateBlogPostDto = {
      title: values.title,
      content: values.content,
      tags: values.tags ?? [],
      categories: values.categories ?? [],
      blogPostStatus: values.blogPostStatus,
    };
    updatePost.mutate(dto, {
      onSuccess: () => {
        showToast("مقاله به‌روزرسانی شد.", "success");
        router.push(ROUTES.blogAdmin);
      },
      onError: (error) => showToast(getApiErrorMessage(error), "error"),
    });
  };

  return (
    <div>
      <Typography variant="h5" sx={{ fontWeight: 700, mb: 2 }}>
        ویرایش مقاله
      </Typography>
      <PostForm
        initial={post}
        isLoading={isLoading}
        isSubmitting={updatePost.isPending}
        onSubmit={handleSubmit}
      />
    </div>
  );
}