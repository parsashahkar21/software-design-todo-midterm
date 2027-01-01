"""Generate editable TikZ source from the domain story definitions."""
import json
from pathlib import Path

def escape(s):
    return s.replace("&",r"\&").replace("<",r"\textless{}").replace(">",r"\textgreater{}").replace("_",r"\_").replace("%",r"\%")
root=Path(__file__).resolve().parent.parent
data=json.loads((root/"docs/domain/stories.json").read_text())
output=root/"docs/domain/rendered"
output.mkdir(exist_ok=True)
for i,(name,actor,objects,a,b,c,d,alt) in enumerate(data,1):
    # Explicit branch placement gives alternative paths a dedicated node.
    s=r"""\documentclass[tikz,border=5pt]{standalone}
\input{diagram-style.tex}
\begin{document}
\begin{tikzpicture}[font=\sffamily\small]
"""
    s+=f"\\node[actor,text width=42mm] (role) at (0,0) {{\\bfseries US{i:02}: {escape(name)}\\\\{escape(actor)}}};\n"
    for num,action in enumerate((a,b,c,d),1):
        s+=f"\\node[actionbox] (s{num}) at (0,{-num*1.26}) {{{num}. {escape(action)}}};\n"
    s+=f"\\node[obj,text width=39mm] (objects) at (5.0,-0.64) {{\\bfseries Work objects\\\\{escape(objects)}}};\n"
    s+=f"\\node[errorbox] (alternative) at (5.0,-3.25) {{\\bfseries Alternative path\\\\{escape(alt)}}};\n"
    s+=r"""\draw[flow] (role)--(s1);
\draw[flow] (s1)--(s2);
\draw[flow] (s2)--(s3);
\draw[flow] (s3)--(s4);
\draw[dep] (s2.north east) -| (objects.south);
\draw[flow,orange!75!black] (s2.east) -- ++(0.36,0) |- (alternative.west);
\draw[flow,orange!75!black] (s3.east) -- ++(0.23,0) |- (alternative.west);
\end{tikzpicture}
\end{document}
"""
    (output/f"story-{i:02}.tex").write_text(s)
