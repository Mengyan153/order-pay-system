<template>
  <svg viewBox="0 0 550 225" aria-hidden="true" fill="none">
    <defs>
      <linearGradient id="lilac" x2=".92" y2="1"><stop stop-color="#f8faff"/><stop offset="1" stop-color="#a8a2ff"/></linearGradient>
      <linearGradient id="casing" x2=".8" y2="1"><stop stop-color="#d8efff"/><stop offset=".42" stop-color="#817bfd"/><stop offset="1" stop-color="#4338af"/></linearGradient>
      <linearGradient id="screen" x2="1" y2=".6"><stop stop-color="#3930a7"/><stop offset=".65" stop-color="#645df6"/><stop offset="1" stop-color="#9181fa"/></linearGradient>
      <linearGradient id="ivory" x2=".75" y2="1"><stop stop-color="#fff"/><stop offset="1" stop-color="#e4e6ff"/></linearGradient>
      <linearGradient id="orange" x2=".85" y2=".8"><stop stop-color="#ffedac"/><stop offset=".45" stop-color="#ffb448"/><stop offset="1" stop-color="#ff8247"/></linearGradient>
      <filter id="soft" x="-60%" y="-80%" width="220%" height="300%"><feGaussianBlur stdDeviation="10"/></filter>
      <pattern id="grid" width="12" height="9" patternUnits="userSpaceOnUse"><rect rx="1.6" width="10" height="6.8" fill="#7975dc"/></pattern>
      <path id="star" d="M0 -12Q1 -1 10 0Q1 1 0 12Q-1 1 -10 0Q-1 -1 0 -12"/>
    </defs>
    <g transform="rotate(-17 282 115)" stroke="white">
      <ellipse cx="282" cy="115" rx="260" ry="80" opacity=".7"/>
      <ellipse cx="282" cy="115" rx="300" ry="98" opacity=".4"/>
      <circle cx="61" cy="73" r="5" fill="#fff"/><circle cx="497" cy="160" r="4" fill="white"/>
    </g>
    <ellipse cx="281" cy="196" rx="139" ry="15" fill="#5843e7" opacity=".24" filter="url(#soft)"/>
    <g transform="matrix(.98 .18 -.2 .96 206 13)">
      <rect x="5" y="-3" width="184" height="125" rx="11" fill="url(#casing)"/>
      <rect width="184" height="125" rx="10" fill="url(#lilac)" stroke="white" stroke-width="1.5"/>
      <rect x="6" y="6" width="172" height="112" rx="7" fill="url(#screen)"/>
      <path d="M13 6H170Q178 6 178 14V77L6 46V14Q6 6 13 6" fill="white" opacity=".09"/>
      <g fill="#e1dcff"><circle cx="17" cy="17" r="2"/><circle cx="24" cy="17" r="2"/><circle cx="31" cy="17" r="2"/></g>
      <path d="M70 45 47 64 70 82 M112 45 135 64 112 82 M100 37 83 90" stroke="white" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/>
    </g>
    <path d="M111 166L182 133L362 166L362 172Q361 175 356 178L283 211Q280 213 272 212L117 180Q110 178 111 166" fill="url(#casing)"/>
    <path d="M113 165L181 132L361 165L281 203Q278 205 272 204L114 171Q107 169 113 165" fill="url(#ivory)" stroke="white" stroke-width="1.4"/>
    <g transform="matrix(.99 .195 -.93 .46 189 138)"><rect width="151" height="44" rx="4" fill="url(#grid)"/><rect x="47" y="49" width="52" height="19" rx="4" fill="#dadbff" stroke="#babdf8"/></g>
    <g transform="translate(117 54) rotate(-13)">
      <rect x="-2" y="4" width="82" height="60" rx="12" fill="#7769e1"/>
      <rect width="82" height="60" rx="12" fill="url(#ivory)" stroke="white" stroke-width="1.3"/>
      <path d="M33 17Q30 15 30 20V40Q30 45 34 43L54 33Q59 30 54 27Z" fill="url(#orange)"/>
    </g>
    <g transform="translate(385 115) rotate(12)">
      <rect x="4" y="3" width="86" height="72" rx="14" fill="#f88533"/>
      <rect width="86" height="72" rx="14" fill="url(#orange)" stroke="#fff4d2" stroke-width="1.8"/>
      <path d="M18 22Q29 19 41 25V53Q29 48 18 51ZM68 22Q57 19 45 25V53Q57 48 68 51Z" fill="white"/>
    </g>
    <use href="#star" x="416" y="45" fill="white"/><use href="#star" x="79" y="135" fill="white"/>
    <use href="#star" x="479" y="99" fill="#8174ef"/><use href="#star" x="191" y="20" fill="#ffb143"/>
  </svg>
</template>
