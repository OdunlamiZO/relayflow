"use client";

// Docs: docs/codebase-components.md#marketing-components
import { useState } from "react";

type Tone = "light" | "dark";

type Props = {
  filename: string;
  content: string;
  tone?: Tone;
};

const TONE_CLASSNAMES: Record<
  Tone,
  { frame: string; bar: string; label: string; button: string; code: string }
> = {
  light: {
    frame: "border-neutral-300 bg-neutral-100",
    bar: "border-neutral-300 bg-neutral-200",
    label: "text-neutral-700",
    button:
      "border-neutral-300 bg-neutral-100 text-neutral-700 hover:border-neutral-400",
    code: "max-h-96 text-neutral-700",
  },
  dark: {
    frame: "border-primary-dark bg-primary-dark",
    bar: "border-primary bg-primary",
    label: "text-tertiary",
    button:
      "border-primary-light bg-primary-light text-neutral-100 hover:border-secondary hover:bg-secondary",
    code: "max-h-[28rem] text-tertiary-light",
  },
};

export function CopyableCodeBlock({
  filename,
  content,
  tone = "light",
}: Props) {
  const [copied, setCopied] = useState(false);
  const classNames = TONE_CLASSNAMES[tone];

  function handleCopy() {
    navigator.clipboard.writeText(content);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  }

  return (
    <div className={`overflow-hidden rounded-xl border ${classNames.frame}`}>
      <div
        className={`flex items-center justify-between border-b px-4 py-2.5 ${classNames.bar}`}
      >
        <span className={`font-mono text-xs font-semibold ${classNames.label}`}>
          {filename}
        </span>

        <button
          type="button"
          onClick={handleCopy}
          className={`rounded-md border px-2.5 py-1 text-xs font-semibold transition-colors ${classNames.button}`}
        >
          {copied ? "Copied" : "Copy"}
        </button>
      </div>

      <pre className={`overflow-auto p-4 text-xs leading-5 ${classNames.code}`}>
        <code>{content}</code>
      </pre>
    </div>
  );
}
